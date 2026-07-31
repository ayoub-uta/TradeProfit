using System;
using System.Diagnostics;
using System.IO;
using System.IO.Compression;
using System.Reflection;
using System.Threading;
using System.Windows.Forms;

[assembly: AssemblyTitle("Trade Profit Portable")]
[assembly: AssemblyDescription("One-file portable launcher for Trade Profit")]
[assembly: AssemblyCompany("Trade Profit")]
[assembly: AssemblyProduct("Trade Profit")]
[assembly: AssemblyVersion("@APP_VERSION@.0")]
[assembly: AssemblyFileVersion("@APP_VERSION@.0")]
[assembly: AssemblyInformationalVersion("@APP_VERSION@")]

internal static class PortableLauncher
{
    private const string AppVersion = "@APP_VERSION@";
    private const string PayloadHash = "@PAYLOAD_SHA256@";
    private const string PayloadResourceName = "TradeProfit.Payload";
    private const string AppExecutableName = "Trade Profit.exe";
    private const long MaximumExtractedBytes = 512L * 1024L * 1024L;
    private const int MaximumEntries = 10000;

    [STAThread]
    private static int Main(string[] args)
    {
        bool selfTest = args != null && args.Length == 1 &&
            String.Equals(args[0], "--portable-self-test", StringComparison.Ordinal);
        try
        {
            string cacheRoot = Path.Combine(
                Environment.GetFolderPath(Environment.SpecialFolder.LocalApplicationData),
                "Trade Profit",
                "portable"
            );
            string appDirectory = Path.Combine(cacheRoot, AppVersion);

            Directory.CreateDirectory(cacheRoot);
            using (Mutex extractionMutex = new Mutex(false, "Local\\TradeProfitPortable-" + AppVersion.Replace('.', '-')))
            {
                bool ownsMutex = false;
                try
                {
                    try
                    {
                        ownsMutex = extractionMutex.WaitOne(TimeSpan.FromMinutes(2));
                    }
                    catch (AbandonedMutexException)
                    {
                        ownsMutex = true;
                    }

                    if (!ownsMutex)
                    {
                        throw new InvalidOperationException("Another Trade Profit launch is still preparing the app.");
                    }

                    EnsurePayload(appDirectory);
                }
                finally
                {
                    if (ownsMutex)
                    {
                        extractionMutex.ReleaseMutex();
                    }
                }
            }

            DeleteOldCaches(cacheRoot, appDirectory);
            if (selfTest)
            {
                return 0;
            }
            LaunchApp(appDirectory, args);
            return 0;
        }
        catch (Exception error)
        {
            if (!selfTest)
            {
                MessageBox.Show(
                    "Trade Profit could not start.\n\n" + error.Message,
                    "Trade Profit",
                    MessageBoxButtons.OK,
                    MessageBoxIcon.Error
                );
            }
            return 1;
        }
    }

    private static void EnsurePayload(string appDirectory)
    {
        string markerPath = Path.Combine(appDirectory, ".payload-sha256");
        string appExecutable = Path.Combine(appDirectory, AppExecutableName);
        string bundledJvm = Path.Combine(appDirectory, "runtime", "bin", "server", "jvm.dll");

        if (File.Exists(markerPath) &&
            String.Equals(File.ReadAllText(markerPath).Trim(), PayloadHash, StringComparison.OrdinalIgnoreCase) &&
            File.Exists(appExecutable) &&
            File.Exists(bundledJvm))
        {
            return;
        }

        if (Directory.Exists(appDirectory))
        {
            Directory.Delete(appDirectory, true);
        }

        string stagingDirectory = appDirectory + ".extracting-" + Guid.NewGuid().ToString("N");
        Directory.CreateDirectory(stagingDirectory);
        try
        {
            ExtractPayload(stagingDirectory);

            string stagedExecutable = Path.Combine(stagingDirectory, AppExecutableName);
            string stagedJvm = Path.Combine(stagingDirectory, "runtime", "bin", "server", "jvm.dll");
            if (!File.Exists(stagedExecutable) || !File.Exists(stagedJvm))
            {
                throw new InvalidDataException("The portable app payload is incomplete.");
            }

            File.WriteAllText(Path.Combine(stagingDirectory, ".payload-sha256"), PayloadHash);
            Directory.Move(stagingDirectory, appDirectory);
        }
        catch
        {
            if (Directory.Exists(stagingDirectory))
            {
                Directory.Delete(stagingDirectory, true);
            }
            throw;
        }
    }

    private static void ExtractPayload(string destinationRoot)
    {
        Stream payload = Assembly.GetExecutingAssembly().GetManifestResourceStream(PayloadResourceName);
        if (payload == null)
        {
            throw new InvalidDataException("The portable app payload is missing.");
        }

        using (payload)
        using (ZipArchive archive = new ZipArchive(payload, ZipArchiveMode.Read, false))
        {
            if (archive.Entries.Count > MaximumEntries)
            {
                throw new InvalidDataException("The portable app payload contains too many files.");
            }

            string rootPrefix = Path.GetFullPath(destinationRoot)
                .TrimEnd(Path.DirectorySeparatorChar, Path.AltDirectorySeparatorChar) + Path.DirectorySeparatorChar;
            long extractedBytes = 0;

            foreach (ZipArchiveEntry entry in archive.Entries)
            {
                extractedBytes += entry.Length;
                if (extractedBytes > MaximumExtractedBytes)
                {
                    throw new InvalidDataException("The portable app payload is unexpectedly large.");
                }

                string relativePath = entry.FullName.Replace('/', Path.DirectorySeparatorChar);
                string destinationPath = Path.GetFullPath(Path.Combine(destinationRoot, relativePath));
                if (!destinationPath.StartsWith(rootPrefix, StringComparison.OrdinalIgnoreCase))
                {
                    throw new InvalidDataException("The portable app payload contains an unsafe path.");
                }

                if (String.IsNullOrEmpty(entry.Name))
                {
                    Directory.CreateDirectory(destinationPath);
                    continue;
                }

                string parent = Path.GetDirectoryName(destinationPath);
                if (!String.IsNullOrEmpty(parent))
                {
                    Directory.CreateDirectory(parent);
                }

                using (Stream input = entry.Open())
                using (FileStream output = new FileStream(destinationPath, FileMode.CreateNew, FileAccess.Write, FileShare.None))
                {
                    input.CopyTo(output);
                }
            }
        }
    }

    private static void LaunchApp(string appDirectory, string[] args)
    {
        string appExecutable = Path.Combine(appDirectory, AppExecutableName);
        ProcessStartInfo startInfo = new ProcessStartInfo
        {
            FileName = appExecutable,
            WorkingDirectory = appDirectory,
            UseShellExecute = false,
            Arguments = JoinArguments(args)
        };
        startInfo.EnvironmentVariables["TRADE_PROFIT_PORTABLE_LAUNCHER"] = Assembly.GetExecutingAssembly().Location;
        startInfo.EnvironmentVariables["TRADE_PROFIT_PORTABLE_VERSION"] = AppVersion;

        if (Process.Start(startInfo) == null)
        {
            throw new InvalidOperationException("Windows did not start Trade Profit.");
        }
    }

    private static string JoinArguments(string[] args)
    {
        if (args == null || args.Length == 0)
        {
            return String.Empty;
        }

        string[] quoted = new string[args.Length];
        for (int index = 0; index < args.Length; index++)
        {
            string value = args[index] ?? String.Empty;
            quoted[index] = "\"" + value.Replace("\\", "\\\\").Replace("\"", "\\\"") + "\"";
        }
        return String.Join(" ", quoted);
    }

    private static void DeleteOldCaches(string cacheRoot, string currentDirectory)
    {
        foreach (string directory in Directory.GetDirectories(cacheRoot))
        {
            if (String.Equals(directory, currentDirectory, StringComparison.OrdinalIgnoreCase))
            {
                continue;
            }

            try
            {
                Directory.Delete(directory, true);
            }
            catch
            {
                // A previous version may still be closing. The next launch will retry cleanup.
            }
        }
    }
}
